package za.co.cyber.systems.food.ordering.foodorderingservice.service;

import com.mongodb.BasicDBObject;
import com.mongodb.DBObject;
import com.mongodb.client.gridfs.model.GridFSFile;
import org.bson.BsonBinarySubType;
import org.bson.types.Binary;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsOperations;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.Photo;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.Video;
import za.co.cyber.systems.food.ordering.foodorderingservice.repo.PhotoRepository;
import za.co.cyber.systems.food.ordering.foodorderingservice.repo.VideoRepository;

import java.io.IOException;

@Service
public class VideoService {
        @Autowired
        private GridFsTemplate  gridFsTemplate;

        @Autowired
        private GridFsOperations gridFsOperations;


        public String addVideo(String title, MultipartFile image){
            DBObject metaData = new BasicDBObject();
            metaData.put("type","video");
            metaData.put("title",title);


            try {
                ObjectId id = gridFsTemplate.store(image.getInputStream() ,image.getName(), image.getContentType(), metaData);
                return id.toString();
            } catch (IOException e) {
              return "Video failed to save!";
            }
        }

        public Video getVideo(String id){
            GridFSFile gridFSFile = gridFsTemplate.findOne(new Query(Criteria.where("_id").is(id)));
            try {
            Video video = new Video();
            video.setTitle(gridFSFile.getMetadata().get("title").toString());

                video.setInputStream(gridFsOperations.getResource(gridFSFile).getInputStream());
                return video;
            } catch (IOException e) {
                return null;
            }

        }
}
